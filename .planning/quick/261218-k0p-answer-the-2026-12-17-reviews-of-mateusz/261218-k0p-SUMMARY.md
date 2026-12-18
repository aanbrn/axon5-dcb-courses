---
phase: quick-261218-k0p
plan: 01
status: complete
subsystem: upstream
tags: [upstream, axon-framework, tag-resolver, review-answers, forum]
requires:
  - phase: UP-0004, UP-0020, UP-0032
    provides: the records of #5387, #5392 and forum topic 6865
provides:
  - answers to every 2026-12-17 review note of MateuszNaKodach on #5392, #5387 and #4995, published
  - the protected hook as the direction of #5387, pending the OK of smcvb
  - a soft invitation to the Axon Framework team in forum topic 6865
affects: [docs/upstream/0004-tag-resolver-value-classes.md, docs/upstream/0020-record-component-tag-resolved-twice.md, docs/upstream/0032-tag-resolver-contract.md]
actuals:
  tasks: 3
  commits: 3
key-files:
  modified:
    - docs/upstream/0004-tag-resolver-value-classes.md
    - docs/upstream/0020-record-component-tag-resolved-twice.md
    - docs/upstream/0032-tag-resolver-contract.md
    - .planning/todos/pending/2026-12-11-analyse-the-full-contract-of-annotationbasedtagresolver-and.md
---

# Quick task 261218-k0p: answer the 2026-12-17 reviews of MateuszNaKodach

## What was done

- #5392: three fork commits (`c75863c106` named-module test of the export check, `4ef6c89278` one `TargetGroup` per
  target, `c4dd063f8b` the 5.5 release notes with three cases), pushed as a fast-forward; four inline replies and a
  body edit posted.
- #5387: two fork commits (`b58282f64e` the default key of a mangled member as core keys it minus the `-<hash>`,
  `d532230b8c` the shorter guide section with both entity id recipes), pushed as a fast-forward; a pull request comment
  that takes the `protected` hook (offered in the description, built by the reviewer) as the direction and asks smcvb
  for his OK, six inline replies and a body edit posted.
- #4995: a reply confirming that nothing is missing.
- Forum topic 6865: a reply to davidjones that invites the team without pressing.
- The reviews were re-requested through the "Re-request review" button, since the API returns 404 for a fork
  contributor.

## Decisions of the author

- The reflection behaviour of `AnnotationBasedTagResolver` is a problem of core; with the hook it stays in one place,
  a copy of the member handling would make two. #5387 does not wait for the forum topic.
- The forum reply asks softly; the team has other priorities.
- #5392 is an optimisation and is named in neither the forum reply nor the #5387 comment.

## Verification

Upstream gates per record (each commit builds, verify on JDK 21, tests on JDK 25, JaCoCo, the IntelliJ formatter,
Qodana with a planted probe, Vale, local CodeRabbit); five fact rounds and five reader rounds on Opus and Codex; every
posted text read back equal; `checkUpstreamRecords`, `spotlessCheck` and `scripts/lint.sh` pass. Findings and their
dispositions are in `findings.md`.

## Next

Wait for smcvb on the hook (#5387), for MateuszNaKodach's reviews, and for the team in topic 6865 (UP-0004 Next steps,
UP-0032; the contract todo comes back with the topic answer).
