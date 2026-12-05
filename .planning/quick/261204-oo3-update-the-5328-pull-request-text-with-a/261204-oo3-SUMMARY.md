---
phase: quick-261204-oo3
plan: 01
subsystem: upstream-records
tags: [upstream, axon-framework, pull-request-draft, UP-0004, UP-0020, documentation]
requires:
  - phase: quick-261204-jph
    provides: Java record re-measurement, census and forced-inline diagnosis
provides:
  - Figure-free pull request body for AxonIQ/AxonFramework#5328 with a qualitative measurement paragraph and a Java record paragraph that references #5372
  - Two dated paragraphs in UP-0004 that keep the figures and log both author decisions
  - UP-0020 relation paragraph brought up to date with the decision on the #5328 pull request
affects: [UP-0004 final review, ADR-0013 step 7 publication]
actuals:
  tokens: 5200
  tasks: 1
  commits: 1
plan_head_before: 51b2aa754f176497dbc2bc9dfbd1ac2d6bf1fb8c
plan_head_after: c6439772c26ea7e0621c6769f4709090cf401d01
tech-stack:
  added: []
  patterns: [dated history is never rewritten, new dated paragraphs correct earlier statements]
key-files:
  created: []
  modified:
    - docs/upstream/0004-tag-resolver-value-classes.md
    - docs/upstream/0020-record-component-tag-resolved-twice.md
key-decisions:
  - "The #5328 pull request body carries no measurement figures; the record keeps all of them (author, 2026-12-04)"
  - "The body states the Java record case qualitatively and references #5372; the code of the #5328 branch is unchanged"
  - "The body paragraph names the three JDK 21 cases with axon-kotlin that the re-measurement found slower (D-05)"
requirements-completed: [UPS-01, UPS-03]
duration: 14min
completed: 2026-12-04
status: complete
---

# Phase quick-261204-oo3 Plan 01: Figure-free #5328 pull request text referencing #5372 Summary

**The unpublished #5328 pull request body now has no measurement figures, states the measured cases qualitatively and the Java record case through #5372, and UP-0004 and UP-0020 log the decisions.**

## Performance

- **Duration:** 14 min
- **Started:** 2026-12-04T11:01:00Z
- **Completed:** 2026-12-04T11:14:50Z
- **Tasks:** 1
- **Files modified:** 2

## Accomplishments

- Body paragraph 7 ("Measured with JMH as the mean time ...") is now the qualitative paragraph T7 and a new paragraph 8 (T8)
  covers the Java record without figures and references #5372; the body has 18 paragraphs, no nanosecond value, no
  interval, no percentage, no run count and no JIT detail, and no member-count wording.
- UP-0004 gained the dated paragraphs R1 (Java record cost on 2026-12-04) and R2 (Figure-free body on 2026-12-04) between
  the last table and the Publication note; every earlier line, the Title, Target and Publication note are byte-identical.
- The UP-0020 relation paragraph is R3; every other line of UP-0020 is byte-identical (its `updated` already equalled the
  execution date), its posted issue block included.
- Nothing was posted: no GitHub write, no Maven run, no benchmark, no change in the clone, its worktrees or the cache.

## Task Commits

1. **Task 1: Make the #5328 body figure-free with the #5372 record paragraph, log both decisions in UP-0004 and update the
   UP-0020 relation paragraph** - `c643977` (docs)

**Plan metadata:** none; the SUMMARY is not committed here (the orchestrator owns it).

## Files Created/Modified

- `docs/upstream/0004-tag-resolver-value-classes.md` - body paragraphs 7 and 8, dated paragraphs R1 and R2
- `docs/upstream/0020-record-component-tag-resolved-twice.md` - relation paragraph R3

## Step B facts (all equal to the planning observations)

- Paragraph 7 before: described the payloads as "a payload with one tagged member" (1 occurrence) and listed "Java records
  on JDK 21" among the no-difference cases (1 occurrence); the record held no mention of 5372.
- `census.txt`: 72 FORK lines; `COUNT 21 base fast=6 slow=18`, `COUNT 21 head fast=1 slow=23`,
  `COUNT 25 base fast=10 slow=2`, `COUNT 25 head fast=0 slow=12`, `GAP fastmax=145.1 slowmin=164.9`.
- Forced-inline `jmh-fl2-25-*-ext-r1..r4.json`: base 125.2 to 125.9, head 128.2 to 129.2.
- `git diff --name-only c810d847a2 29ac5ccabd` and the diff of `29ac5ccabd` against `c3ecd4a9cb` over the 17 branch files
  list only `KotlinReflectPropertyAccessStrategy.kt` and its test.
- Tag checks print `PAYLOAD JAVA_RECORD TAGS courseId=c-1 PROPERTY MethodAccessedProperty`.
- Re-measurement table verdicts: slower exactly for `21 with` Kotlin property, Kotlin value class property and Java field
  with getter; all other rows `same`.
- #5372 is OPEN and contains both phrases; the author's items created since 2026-12-04 are exactly 5372; the branch head
  is `c3ecd4a9cb2c7f0c222b816af7ed8cf63e80e9ec`.

## Body paragraphs before and after

Before, paragraph 7:

> Measured with JMH as the mean time to resolve the tags of a payload with one tagged member, with 99% confidence
> intervals over six single-fork runs per side on JDK 21 and four on JDK 25, the time rose on JDK 21 with `axon-kotlin`
> from 112.0 +/- 7.7 ns to 126.1 +/- 1.8 ns for a Kotlin property, from 114.9 +/- 7.8 ns to 145.9 +/- 8.7 ns for a Kotlin
> value class property, and from 113.3 +/- 5.3 ns to 122.5 +/- 4.8 ns for a Java field with a getter, which is the cost
> of calling the getter, and for the value class of boxing its value, instead of reading the field. Java fields without
> an accessor and Java records on JDK 21, every payload on JDK 25 with `axon-kotlin`, and every payload on JDK 21 and JDK
> 25 without `axon-kotlin` showed no significant difference. The JMH benchmark behind these numbers is not included,
> because the repository has no JMH setup; it is available on request.

After, paragraph 7 (T7):

> Measured with JMH on JDK 21 and JDK 25, each with and without `axon-kotlin`, for a Kotlin property, a Kotlin value class
> property, a Java field without an accessor, a Java field with a getter and a Java record: on JDK 21 with `axon-kotlin`,
> resolving the tags of the Kotlin property, the Kotlin value class property and the Java field with a getter took longer,
> which is the cost of calling the getter, and for the value class of boxing its value, instead of reading the field.
> Every other case except the Java record showed no significant difference; the Java record is covered in the next
> paragraph. The JMH benchmark is not included, because the repository has no JMH setup; it is available on request.

After, paragraph 8 (T8, new):

> For Java records, this change cannot be as efficient as it could be. `javac` copies the `@EventTag` of a record
> component to the private field and to the implicitly declared accessor, so the resolver treats each tagged component as
> two tagged members and evaluates both on every call, and with this change it reads both through the accessor. That
> double evaluation already happens on `main` and is reported in #5372, which proposes to evaluate each record component
> once. This pull request does not change that and adds only a small cost of its own.

## Dated record paragraphs as committed

R1 (Java record cost on 2026-12-04) and R2 (Figure-free body on 2026-12-04) are committed in
`docs/upstream/0004-tag-resolver-value-classes.md` directly before the "Publication note: " paragraph, with the wording of
the plan; the verify compares their required tokens and line limits. R3, the UP-0020 relation paragraph as committed:

> Relation to UP-0004 and #5328 (see [UP-0004](0004-tag-resolver-value-classes.md)): the duplicate exists on `main`
> independent of #5328. The branch for #5328 reads a tagged field through its accessor where one exists, and the trial of
> quick task 261204-jph skipped the record field member on that branch. The author decided on 2026-12-04 not to adopt that
> change (candidate a of the trial): the code of the #5328 branch is unchanged, and the pull request text for #5328, not
> yet opened, now references AxonIQ/AxonFramework#5372 for the double evaluation of a record component.

## Decisions Made

- Followed D-01 to D-09 of the plan. The qualitative body paragraph names the three slower JDK 21 cases (D-05) instead
  of the coordinator's suggested "no significant difference except Java records" wording, because the re-measurement
  found those three cases slower at 99% and the shorter wording would be false. This was planned and accepted by the
  orchestrator, not an executor deviation.
- The clause "adds only a small cost of its own" rests on the forced-inline comparison on Temurin 25 only (about 3
  nanoseconds); R2 records that basis and that the Temurin 21 own cost was not isolated.

## Deviations from Plan

None - plan executed exactly as written. The `updated:` front matter keys of both records already equalled the execution
date (2026-12-04), so they did not change.

## Issues Encountered

None. The worktree sandbox refused compound shell commands with `cd` and git, so the verify script was extracted from the
plan with plain separate commands; the script itself is the plan's command verbatim.

## Verification

- `bash /private/tmp/claude-501/s/966244388832/scratchpad/oo3/verify.sh` (the plan's `<automated>` command verbatim, run
  from the worktree root): `ALL OK`, on commit `c643977`. It includes `vale` (0 errors, 0 warnings), `typos`,
  `editorconfig-checker`, `mise x -- ./gradlew checkUpstreamRecords spotlessCheck --console=plain` (`BUILD SUCCESSFUL`), the
  snapshot, branch head, upstream-items and no-newer-file gates, and the two-file commit gate.
- `mise x -- ./gradlew spotlessApply --console=plain`: `BUILD SUCCESSFUL`, no file reformatted.
- The pre-commit hook (format, gitleaks, reuse, typos, vale) passed on the commit.
- No Kotlin or Gradle file changed, so no module check and no Qodana run was required.

## User Setup Required

None - no external service configuration required.

## Next Phase Readiness

- The orchestrator runs the single final review (round type "final review", unchanged `REVIEW-BRIEF.md`, with the reviewer
  told to read #5372), then the author approves the final diff and text before step 7 of ADR-0013. Nothing was posted.

## Self-Check: PASSED

- `docs/upstream/0004-tag-resolver-value-classes.md` and `docs/upstream/0020-record-component-tag-resolved-twice.md`: FOUND
- Commit `c643977`: FOUND on `worktree-agent-a08ae8430eb2c287f` (1 commit since `51b2aa7`)

---
*Phase: quick-261204-oo3*
*Completed: 2026-12-04*
