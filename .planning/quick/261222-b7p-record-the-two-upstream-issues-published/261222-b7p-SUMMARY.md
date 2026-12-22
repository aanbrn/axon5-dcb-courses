---
phase: quick-261222-b7p
plan: 01
subsystem: upstream-records
tags: [upstream, axoniq-testcontainer, kotlin-tag-resolver, adr-0030, adr-0013]

requires:
  - phase: quick-261221-x4s
    provides: the upstream records and the work plan that this task extends
provides:
  - UP-0037, the record of the compile-scoped axoniq-testcontainer dependency and AxonIQ/axoniq-framework#889
  - UP-0004 section on AxonIQ/AxonFramework#5421 and the reply 5010200101, with the request of 2026-12-18 answered
  - work plan units G7a and U3 done, their Waits rows current, G7 citing UP-0037
  - classpath todo pointing to UP-0037
affects: [G7 exclusion of axoniq-testcontainer, U1, U2, upstream status reports]

actuals:
  tokens: 7200
  tasks: 3
  commits: 3

plan_head_before: 40564f99648be97e417b8aaf6361c16698bfe7dd
plan_head_after: a0ab9afab5fcbf5533067c39a77dfeea8067bea1

tech-stack:
  added: []
  patterns:
    - "posted upstream texts kept byte for byte in a prettier-ignore four-backtick markdown fence and compared with the live body"

key-files:
  created:
    - docs/upstream/0037-axoniq-testcontainer-compile-scope.md
  modified:
    - docs/upstream/0004-tag-resolver-value-classes.md
    - .planning/notes/2026-12-20-full-work-plan-to-phase-4.md
    - .planning/todos/pending/2026-12-17-keep-axoniq-testcontainer-off-the-runtime-classpath.md

key-decisions:
  - "UP-0037 stays workaround: false until unit G7 adds the exclusion and its marker (ADR-0013, Markers)"
  - "Each fact has one owner: UP-0037 for the defect and #889, UP-0004 for #5421 and the reply, the work plan for the unit state and waits (ADR-0029)"

requirements-completed: [UPS-01, UPS-03]

duration: 14min
completed: 2026-12-22
status: complete
---

# Quick Task 261222-b7p: Record the two upstream issues published on 2026-12-22 Summary

**UP-0037 records the compile-scoped `axoniq-testcontainer` dependency (AxonIQ/axoniq-framework#889), UP-0004 records the
opt-in issue AxonIQ/AxonFramework#5421 and its reply, and the work plan marks G7a and U3 done with their waits.**

## Performance

- **Duration:** 14 min
- **Started:** 2026-12-22T01:44:35Z
- **Completed:** 2026-12-22T01:59Z
- **Tasks:** 3
- **Files modified:** 4 outside `.planning/quick/` (1 created, 3 modified)

## Accomplishments

- UP-0037 (`status: reported`, `workaround: false`): symptom with the impact on `:command-service`, the reproducer
  numbers (21 jars, 66,476,940 against 39,379,484 bytes), the root cause linked at the tag `axoniq-5.4.3` and at `main`
  `0c5ac52f`, the facts for the author on `@ServiceConnection`, the two searches, the published title and body equal to
  the live issue, and the review table of 11 findings with their dispositions.
- UP-0004: new last section with the request it answers, a review table of 16 rows, the approval, both posted texts
  equal to the live bodies of #5421 and review comment 5010200101, and the next step; item 3 of the Next steps of
  2026-12-21 is done; Prior reports has the search before #5421; `upstream` lists #5421.
- Work plan: G7a and U3 done with their links, Waits rows of G7a and U3 name Axoniq's answer on #889 and the maintainers'
  answer on #5421, G7 cites UP-0037. The classpath todo has the section "Recorded (2026-12-22)" and stays pending.
- Nothing was posted, edited or pushed upstream: only `gh api --method GET` reached GitHub.

## Task Commits

1. **Task 1: UP-0037 with the published #889 text** - `f436f22f` (docs)
2. **Task 2: #5421, the reply and their reviews in UP-0004** - `350caad4` (docs)
3. **Task 3: G7a and U3 done in the work plan, todo points to UP-0037** - `a0ab9afa` (docs)

**Plan metadata:** not committed (SUMMARY.md, STATE.md and PLAN.md are left to the orchestrating session).

## Live values against the plan (read 2026-12-22, 01:44Z to 01:48Z; state again at 01:58Z)

| Fact | Plan | Live | Difference |
| --- | --- | --- | --- |
| #889 title, created, state, labels, comments | as in the plan, 00:40:53Z, open, none, 0 | same, still open with 0 comments at 01:58Z | none |
| #889 body against I2 | equal | equal (the `gh --jq` output ends in one extra newline, which `$(...)` strips) | none |
| #5421 title, created, state, labels, comments | as in the plan, 01:01:27Z, open, none, 0 | same, still open with 0 comments at 01:58Z | none |
| #5421 body against I3, reply 5010200101 against I4 | equal | equal | none |
| Reply 5010200101 | 01:04:08Z, `in_reply_to_id` 4966347274 | same | none |
| Comment 4966347274 (MateuszNaKodach) | "the key already names the type" | same text, created 2026-12-17T17:32:24Z | the comment is of 2026-12-17; the request of 2026-12-18 is his inline reply 4978804602, as UP-0004 already says |
| POM lines at `axoniq-5.4.3` | autoconfigure 224-229 compile, 235-245 optional; testcontainer POM gson 38-41, testcontainers 43-48, junit 50-54, awaitility 55-59; connector 75-80 test | same | none |
| `main` of axoniq-framework | `0c5ac52f` (2026-12-21T10:59:19Z), lines 235-240 | same | none |
| #566, #221, #3761 | closed PR 2026-10-01, open issue since 2026-07-07, open issue since 2025-10-08 | same | none |
| Runtime classpath of `:command-service` | `axoniq-testcontainer` 5.4.3, `testcontainers` 2.0.5, JUnit at 6.1.3 (requested 6.0.3), `awaitility` 4.3.0, `gson` on two paths | same; `gson` 2.14.0, once directly under `axoniq-testcontainer` and once through `axon-server-connector`, `axonserver-connector-java`, `grpc-netty-shaded` and `grpc-core` | none |

## Corrections of the objective applied

- Gson: UP-0037 says that the `axoniq-testcontainer` POM declares `gson` as well, but `grpc-core` of
  `axon-server-connector` brings it too, so the exclusion leaves it in. The todo has the correction to its Problem. The
  live dependency tree confirms the second path.
- Dates in UTC: the searches and reviews of #889 are dated 2026-12-21, the approval is mentioned only as before the
  publication at 00:40:53Z on 2026-12-22, the reviews of #5421 and the reply are dated 2026-12-22.
- Searches: the search before drafting (about 23:30Z, 2026-12-21) and its repeat by the Opus fact pass are recorded in
  that order in UP-0037; the search before #5421 is recorded in UP-0004 with the note that the reply ran no search.
- Front matter of UP-0004: #5421 added to `upstream`, `updated` moved to 2026-12-22 (unquoted as before).

## Deviations from Plan

None - plan executed exactly as written. Two things happened inside the tasks and are listed under Issues Encountered.

## Issues Encountered

- Task 1, first commit attempt: the pre-commit hook rejected the record with seven Vale findings (`Gson`, `Testcontainer`
  and `testcontainers` as prose words). Fixed in the text by the order of `verify-before-commit`: `gson` and the two
  upstream titles went into code spans; the posted text and title were not touched. The retried commit passed.
- Task 3, first run of the verify command: it failed because "done on" and "2026-12-22" sat on two lines in the G7a done
  marker. The line was rewrapped and the unpushed commit amended (the hash is now `a0ab9afa`); the verify command then
  passed on the committed content.
- Vale prints three pre-existing `Google.FirstPerson` warnings for `docs/agent-skills-survey.md`; they are warnings, not
  errors, and outside this task.

## Verification

| Command | Result | Commit |
| --- | --- | --- |
| Task 1 verify (front matter, live title and body equality, section checks, no local paths, no number sign in the message) | exit 0 | `f436f22f` |
| `mise x -- ./gradlew checkUpstreamRecords spotlessCheck --console=plain -q` | exit 0 | `f436f22f` |
| `mise x -- scripts/lint.sh editorconfig reuse typos vale latin-script eol` | 6 steps passed, 0 failed | `f436f22f` |
| Task 2 verify (last heading, 16 review rows, 2 fences, fenced texts equal to live #5421 body and reply body, live title, step 3, Prior reports, front matter, at most 5 deleted lines, no local paths) | exit 0 | `350caad4` |
| `mise x -- ./gradlew checkUpstreamRecords spotlessCheck --console=plain -q` | exit 0 | `350caad4` |
| `mise x -- scripts/lint.sh editorconfig typos vale latin-script eol` | 5 steps passed, 0 failed | `350caad4` |
| Task 3 verify (G7a, G7 and U3 markers, Waits rows, todo section, at most 10 deleted lines in the note and none in the todo, only the four files outside `.planning/quick/`, no number sign in the messages) | exit 0 | `a0ab9afa` |
| `mise x -- ./gradlew checkUpstreamRecords spotlessCheck --console=plain -q` | exit 0 | `a0ab9afa` |
| `mise x -- scripts/lint.sh` (all 17 steps, shell tests 70 passed, 0 failed) | 17 steps passed, 0 failed | `a0ab9afa` |
| `mise x -- ./gradlew :command-service:dependencies --configuration runtimeClasspath --console=plain` (read-only fact check) | `BUILD SUCCESSFUL`, exit 0 | `40564f99` |

No Kotlin or Gradle file changed, so Qodana and the module checks do not apply.

## Decisions for the author

None. The live reads raised no decision. For information: UP-0037 and UP-0004 now state that #889 awaits Axoniq's answer
and #5421 the maintainers' answer; each answer gets a reply as ADR-0030 says when it arrives.

## Known Stubs

None.

## Threat Flags

None. No network endpoint, auth path or schema changed; only Markdown records and planning notes.

## Self-Check: PASSED

- FOUND: `docs/upstream/0037-axoniq-testcontainer-compile-scope.md`
- FOUND: `docs/upstream/0004-tag-resolver-value-classes.md`
- FOUND: `.planning/notes/2026-12-20-full-work-plan-to-phase-4.md`
- FOUND: `.planning/todos/pending/2026-12-17-keep-axoniq-testcontainer-off-the-runtime-classpath.md`
- FOUND commits `f436f22f`, `350caad4`, `a0ab9afa`; `git rev-list --count 40564f99..HEAD` is 3.
