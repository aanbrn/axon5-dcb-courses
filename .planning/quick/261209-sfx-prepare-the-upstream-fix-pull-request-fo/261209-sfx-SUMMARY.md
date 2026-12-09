---
phase: quick-261209-sfx
plan: 01
subsystem: upstream-records
tags: [upstream, docs, axon, tag-resolver]
requires: []
provides:
  - Upstream fix branch for AxonIQ/AxonFramework#5372, one commit 72c77cc9b5, all gates green, not pushed
  - UP-0020 records the maintainer invitation, the three design rounds, the gates, the CodeRabbit runs and the pull request draft
affects: [docs/upstream]
key-files:
  modified:
    - docs/upstream/0020-record-component-tag-resolved-twice.md
decisions:
  - The final design does not use collectMatchingMethodsAndFields, which the issue comments suggested, because the helper drops record fields together with keys only the field carries; recommended by the agent, accepted by the author
  - The resolver groups tagged declarations by the member they come down to (dispatch target, or the tagged accessor of a record component) and reads each group once, keeping every declaration's keys
  - The main session edited the upstream clone itself, because the GSD worktree path guard blocked the isolated executor (author's decision)
metrics:
  tasks: 3
  commits: 1
  completed: "2026-12-10"
status: complete
---

# Phase quick-261209-sfx Plan 01: Upstream fix pull request for AxonIQ/AxonFramework#5372 Summary

The fix branch for #5372 is ready for the author's approval: one commit, `72c77cc9b5` "[#5372] Read a tagged record
component or method once", on `upstream/main` `0640e63a64`, with every gate green on its head and nothing pushed.
UP-0020 records the work and holds the pull request draft.

## Course of the task

1. The first design changed `ReflectionUtils.collectMatchingMethodsAndFields` and used it in the resolver. The first
   independent review found that a record implementing a tagged interface method lost its component tag and that
   `AnnotatedEntityMetamodel` would become inconsistent.
2. The second design used the helper unchanged and added back the fields it drops. The second review found that keys
   only the field carries were lost.
3. The final design groups the tagged declarations by the member they come down to and reads each group once. Reviews
   three to six and CodeRabbit runs 8 and 11 found a module-access regression, single-pass `Iterable` handling and
   element reuse, all fixed with tests or probes; the last two reviews found no major finding.

## Gates on the head 72c77cc9b5

- Six new tests fail on the base; 41 tests in `AnnotationBasedTagResolverTest` pass on Temurin 21 and 25.
- `./mvnw -pl eventsourcing,modelling,test -am verify` on Temurin 21 and the `javadoc` profile: successful.
- JaCoCo: 53 of 53 changed lines covered. Qodana with the planted probe: 0 problems.
- IntelliJ formatter: only the new `@interface CourseRef` line, which follows the file's existing style.
- CodeRabbit run 17 with `--fresh`: no new findings; the only stored finding (run 11) is fixed.

## Deviations

- The executor could not run in an isolated worktree (path guard); the main session did the work.
- `final.sh` carried a fresh CodeRabbit run left from the first design, which used up the OSS limit and overwrote the
  output of run 5; the line was removed and the record says so.

## Open points for the author's approval

- The preference for a declaration that needs no `setAccessible` shows only in a named module, so it is checked by
  probes, not by a unit test.
- The null and empty-collection accessor case and the accessor named in a read failure have no test of their own.

## Self-Check: PASSED

- `docs/upstream/0020-record-component-tag-resolved-twice.md` passes `checkUpstreamRecords`, Spotless, Vale, typos and
  editorconfig-checker; its pull request draft equals the body file byte for byte.
